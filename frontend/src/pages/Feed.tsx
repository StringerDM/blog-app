import { FormEvent, useCallback, useEffect, useState } from 'react'
import type { UIEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../app/AuthProvider'
import { apiRequest, ApiError } from '../shared/api'

interface Post {
    id: number
    title: string
    content: string
    visibility: string
    createdAt: string
    updatedAt?: string | null
    authorId: number
    authorUsername: string
}

interface UserListItem {
    id: number
    username: string
    email: string
    subscribed: boolean
}

interface PublicPostsResponse {
    page: number
    size: number
    hasMore: boolean
    posts: Post[]
}

export default function Feed() {
    const navigate = useNavigate()
    const { user, loading } = useAuth()
    const [posts, setPosts] = useState<Post[]>([])
    const [postsLoading, setPostsLoading] = useState(true)
    const [postsError, setPostsError] = useState<string | null>(null)
    const [postActionError, setPostActionError] = useState<string | null>(null)

    const [feedPosts, setFeedPosts] = useState<Post[]>([])
    const [feedLoading, setFeedLoading] = useState(true)
    const [feedError, setFeedError] = useState<string | null>(null)

    const [isModalOpen, setIsModalOpen] = useState(false)
    const [editingPost, setEditingPost] = useState<Post | null>(null)
    const [title, setTitle] = useState('')
    const [content, setContent] = useState('')
    const [visibility, setVisibility] = useState<'PUBLIC' | 'REQUEST_ONLY'>('PUBLIC')
    const [submitError, setSubmitError] = useState<string | null>(null)
    const [submitting, setSubmitting] = useState(false)
    const [deletingPostId, setDeletingPostId] = useState<number | null>(null)

    const [isUsersModalOpen, setIsUsersModalOpen] = useState(false)
    const [users, setUsers] = useState<UserListItem[]>([])
    const [usersLoading, setUsersLoading] = useState(false)
    const [usersError, setUsersError] = useState<string | null>(null)
    const [subscriptionInProgress, setSubscriptionInProgress] = useState<number | null>(null)

    const [isPublicModalOpen, setIsPublicModalOpen] = useState(false)
    const [publicPosts, setPublicPosts] = useState<Post[]>([])
    const [publicPage, setPublicPage] = useState(0)
    const [publicHasMore, setPublicHasMore] = useState(false)
    const [publicLoading, setPublicLoading] = useState(false)
    const [publicError, setPublicError] = useState<string | null>(null)

    useEffect(() => {
        if (!loading && !user) {
            navigate('/login', { replace: true })
        }
    }, [user, loading, navigate])

    useEffect(() => {
        if (!user) {
            return
        }
        const loadPosts = async () => {
            setPostsLoading(true)
            setPostsError(null)
            try {
                const data = await apiRequest<Post[]>('/api/posts')
                setPosts(data)
            } catch (error) {
                if (error instanceof ApiError) {
                    setPostsError(error.message)
                } else {
                    setPostsError('Failed to load posts')
                }
            } finally {
                setPostsLoading(false)
            }
        }
        const loadFeed = async () => {
            setFeedLoading(true)
            setFeedError(null)
            try {
                const data = await apiRequest<Post[]>('/api/posts/feed')
                setFeedPosts(data)
            } catch (error) {
                if (error instanceof ApiError) {
                    setFeedError(error.message)
                } else {
                    setFeedError('Failed to load subscriptions')
                }
            } finally {
                setFeedLoading(false)
            }
        }
        void loadPosts()
        void loadFeed()
    }, [user])

    const fetchPublicPosts = useCallback(async (pageToLoad: number, append: boolean) => {
        if (publicLoading) {
            return
        }
        setPublicLoading(true)
        setPublicError(null)
        try {
            const data = await apiRequest<PublicPostsResponse>(`/api/posts/public?page=${pageToLoad}&size=20`)
            setPublicPosts(prev => (append ? [...prev, ...data.posts] : data.posts))
            setPublicPage(data.page)
            setPublicHasMore(data.hasMore)
        } catch (error) {
            if (error instanceof ApiError) {
                setPublicError(error.message)
            } else {
                setPublicError('Failed to load public posts')
            }
        } finally {
            setPublicLoading(false)
        }
    }, [publicLoading])

    const handleOpenPublicModal = () => {
        setIsPublicModalOpen(true)
        setPublicPosts([])
        setPublicPage(0)
        setPublicHasMore(false)
        setPublicError(null)
        void fetchPublicPosts(0, false)
    }

    const handleClosePublicModal = () => {
        setIsPublicModalOpen(false)
    }

    const handlePublicScroll = (event: UIEvent<HTMLDivElement>) => {
        if (!publicHasMore || publicLoading) {
            return
        }
        const target = event.currentTarget
        if (target.scrollHeight - target.scrollTop - target.clientHeight < 64) {
            void fetchPublicPosts(publicPage + 1, true)
        }
    }

    const handleOpenModal = (post?: Post) => {
        setIsModalOpen(true)
        setSubmitError(null)
        setPostActionError(null)
        if (post) {
            setEditingPost(post)
            setTitle(post.title)
            setContent(post.content)
            setVisibility(post.visibility === 'REQUEST_ONLY' ? 'REQUEST_ONLY' : 'PUBLIC')
        } else {
            setEditingPost(null)
            setTitle('')
            setContent('')
            setVisibility('PUBLIC')
        }
    }

    const handleCloseModal = () => {
        if (submitting) {
            return
        }
        setIsModalOpen(false)
        setEditingPost(null)
    }

    const handleOpenUsersModal = () => {
        setIsUsersModalOpen(true)
        setUsersError(null)
        setUsersLoading(true)
        void apiRequest<UserListItem[]>('/api/users')
            .then(data => {
                setUsers(data)
            })
            .catch(error => {
                if (error instanceof ApiError) {
                    setUsersError(error.message)
                } else {
                    setUsersError('Failed to load users')
                }
            })
            .finally(() => {
                setUsersLoading(false)
            })
    }

    const handleCloseUsersModal = () => {
        if (subscriptionInProgress !== null) {
            return
        }
        setIsUsersModalOpen(false)
    }

    const handleSubmitPost = async (event: FormEvent) => {
        event.preventDefault()
        setSubmitError(null)
        setPostActionError(null)
        setSubmitting(true)
        try {
            const payload = { title, content, visibility }
            let data: Post
            if (editingPost) {
                data = await apiRequest<Post>(`/api/posts/${editingPost.id}`, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload),
                })
                setPosts(prev => prev.map(post => (post.id === data.id ? data : post)))
                setPublicPosts(prev => (
                    data.visibility === 'PUBLIC'
                        ? prev.map(post => (post.id === data.id ? data : post))
                        : prev.filter(post => post.id !== data.id)
                ))
            } else {
                data = await apiRequest<Post>('/api/posts', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload),
                })
                setPosts(prev => [data, ...prev])
                if (data.visibility === 'PUBLIC') {
                    setPublicPosts(prev => [data, ...prev.filter(post => post.id !== data.id)])
                }
            }
            setIsModalOpen(false)
            setEditingPost(null)
            setTitle('')
            setContent('')
            setVisibility('PUBLIC')
        } catch (error) {
            if (error instanceof ApiError) {
                if (error.body?.errors) {
                    const firstError = Object.values(error.body.errors)[0]
                    setSubmitError(firstError || error.message)
                } else {
                    setSubmitError(error.message)
                }
            } else {
                setSubmitError(editingPost ? 'Failed to update post' : 'Failed to create post')
            }
        } finally {
            setSubmitting(false)
        }
    }

    const handleEditPost = (post: Post) => {
        handleOpenModal(post)
    }

    const handleDeletePost = async (postId: number) => {
        if (deletingPostId !== null) {
            return
        }
        setPostActionError(null)
        setDeletingPostId(postId)
        try {
            await apiRequest<void>(`/api/posts/${postId}`, {
                method: 'DELETE',
            })
            setPosts(prev => prev.filter(post => post.id !== postId))
            setPublicPosts(prev => prev.filter(post => post.id !== postId))
            if (editingPost && editingPost.id === postId) {
                setEditingPost(null)
                setIsModalOpen(false)
                setTitle('')
                setContent('')
                setVisibility('PUBLIC')
                setSubmitError(null)
            }
        } catch (error) {
            if (error instanceof ApiError) {
                setPostActionError(error.message)
            } else {
                setPostActionError('Failed to delete post')
            }
        } finally {
            setDeletingPostId(null)
        }
    }

    const renderPost = (post: Post, highlightAuthor = false) => {
        const isOwner = highlightAuthor && user && post.authorId === user.id
        return (
            <li key={post.id} className="border rounded-md p-4">
                <div className="flex items-start justify-between gap-2">
                    <h2 className="text-lg font-semibold">{post.title}</h2>
                    {isOwner && (
                        <div className="flex gap-2">
                            <button
                                className="text-sm px-2 py-1 border rounded-md"
                                aria-label="Edit post"
                                onClick={() => handleEditPost(post)}
                            >
                                ✏️
                            </button>
                            <button
                                className="text-sm px-2 py-1 border rounded-md"
                                aria-label="Delete post"
                                onClick={() => handleDeletePost(post.id)}
                                disabled={deletingPostId === post.id}
                            >
                                {deletingPostId === post.id ? '…' : '🗑️'}
                            </button>
                        </div>
                    )}
                </div>
                <PostContent
                    post={post}
                    currentUserId={user?.id ?? null}
                    highlightSelf={highlightAuthor}
                />
            </li>
        )
    }

    const handleSubscribe = async (targetUserId: number) => {
        if (subscriptionInProgress !== null || users.find(u => u.id === targetUserId)?.subscribed) {
            return
        }
        setUsersError(null)
        setSubscriptionInProgress(targetUserId)
        try {
            await apiRequest<void>(`/api/users/${targetUserId}/subscribe`, {
                method: 'POST',
            })
            setUsers(prev => prev.map(userItem => userItem.id === targetUserId ? { ...userItem, subscribed: true } : userItem))
        } catch (error) {
            if (error instanceof ApiError) {
                setUsersError(error.message)
            } else {
                setUsersError('Failed to subscribe')
            }
        } finally {
            setSubscriptionInProgress(null)
        }
    }

    if (loading) {
        return <p>Loading...</p>
    }

    return (
        <div>
            <div className="flex items-center justify-between mb-4">
                <h1 className="text-xl font-semibold">My Posts</h1>
                <div className="flex gap-2">
                    <button className="border rounded-md px-4 py-2" onClick={handleOpenPublicModal}>
                        Public posts
                    </button>
                    <button className="border rounded-md px-4 py-2" onClick={handleOpenUsersModal}>
                        Find users
                    </button>
                    <button className="border rounded-md px-4 py-2" onClick={() => handleOpenModal()}>
                        Write post
                    </button>
                </div>
            </div>

            {postActionError && <p className="text-red-500 text-sm mb-3">{postActionError}</p>}

            {postsLoading ? (
                <p>Loading posts...</p>
            ) : postsError ? (
                <p className="text-red-500">{postsError}</p>
            ) : posts.length === 0 ? (
                <p>No posts yet. Click "Write post" to share something!</p>
            ) : (
                <ul className="space-y-4">
                    {posts.map(post => renderPost(post, true))}
                </ul>
            )}

            <section className="mt-8">
                <h2 className="text-xl font-semibold mb-3">From subscriptions</h2>
                {feedLoading ? (
                    <p>Loading feed...</p>
                ) : feedError ? (
                    <p className="text-red-500">{feedError}</p>
                ) : feedPosts.length === 0 ? (
                    <p>No posts from your subscriptions yet.</p>
                ) : (
                    <ul className="space-y-4">
                        {feedPosts.map(post => renderPost(post))}
                    </ul>
                )}
            </section>

            {isPublicModalOpen && (
                <div className="fixed inset-0 bg-black/40 flex items-center justify-center">
                    <div className="bg-white rounded-md shadow-lg w-full max-w-3xl p-6">
                        <div className="flex items-center justify-between mb-4">
                            <h2 className="text-lg font-semibold">Public posts</h2>
                            <button className="px-3 py-1 text-sm" onClick={handleClosePublicModal}>
                                Close
                            </button>
                        </div>
                        {publicError && <p className="text-red-500 text-sm mb-3">{publicError}</p>}
                        <div className="max-h-[520px] overflow-y-auto pr-1" onScroll={handlePublicScroll}>
                            {publicLoading && publicPosts.length === 0 ? (
                                <p>Loading...</p>
                            ) : publicPosts.length === 0 ? (
                                <p>No public posts yet.</p>
                            ) : (
                                <ul className="space-y-4">
                                    {publicPosts.map(post => renderPost(post))}
                                </ul>
                            )}
                            {publicLoading && publicPosts.length > 0 && (
                                <p className="text-center text-sm text-gray-500 py-2">Loading more...</p>
                            )}
                            {!publicLoading && !publicHasMore && publicPosts.length > 0 && (
                                <p className="text-center text-sm text-gray-500 py-2">No more posts</p>
                            )}
                        </div>
                    </div>
                </div>
            )}

            {isModalOpen && (
                <div className="fixed inset-0 bg-black/40 flex items-center justify-center">
                    <div className="bg-white rounded-md shadow-lg w-full max-w-lg p-6">
                        <h2 className="text-lg font-semibold mb-4">{editingPost ? 'Edit post' : 'Create post'}</h2>
                        <form onSubmit={handleSubmitPost} className="space-y-3">
                            <input
                                className="w-full border rounded-md p-2"
                                placeholder="Title"
                                value={title}
                                onChange={e => setTitle(e.target.value)}
                                disabled={submitting}
                            />
                            <textarea
                                className="w-full border rounded-md p-2 min-h-[160px]"
                                placeholder="What's on your mind?"
                                value={content}
                                onChange={e => setContent(e.target.value)}
                                disabled={submitting}
                            />
                            <div>
                                <label className="text-sm font-medium">Visibility</label>
                                <select
                                    className="w-full border rounded-md p-2 mt-1"
                                    value={visibility}
                                    onChange={e => setVisibility(e.target.value as 'PUBLIC' | 'REQUEST_ONLY')}
                                    disabled={submitting}
                                >
                                    <option value="PUBLIC">Public</option>
                                    <option value="REQUEST_ONLY">Request only</option>
                                </select>
                            </div>
                            {submitError && <p className="text-red-500 text-sm">{submitError}</p>}
                            <div className="flex justify-end gap-2">
                                <button type="button" className="px-4 py-2" onClick={handleCloseModal} disabled={submitting}>
                                    Cancel
                                </button>
                                <button className="border rounded-md px-4 py-2" type="submit" disabled={submitting}>
                                    {submitting ? 'Saving...' : editingPost ? 'Update' : 'Publish'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {isUsersModalOpen && (
                <div className="fixed inset-0 bg-black/40 flex items-center justify-center">
                    <div className="bg-white rounded-md shadow-lg w-full max-w-lg p-6">
                        <h2 className="text-lg font-semibold mb-4">Discover users</h2>
                        {usersLoading ? (
                            <p>Loading...</p>
                        ) : (
                            <>
                                {usersError && <p className="text-red-500 text-sm mb-3">{usersError}</p>}
                                {users.length === 0 ? (
                                    <p>No other users found yet.</p>
                                ) : (
                                    <ul className="space-y-3 max-h-[320px] overflow-y-auto">
                                        {users.map(userItem => (
                                            <li key={userItem.id} className="border rounded-md p-3 flex items-center justify-between">
                                                <div>
                                                    <p className="font-medium">{userItem.username}</p>
                                                    <p className="text-sm text-gray-500">{userItem.email}</p>
                                                </div>
                                                <button
                                                    className="border rounded-md px-3 py-1"
                                                    disabled={userItem.subscribed || subscriptionInProgress === userItem.id}
                                                    onClick={() => handleSubscribe(userItem.id)}
                                                >
                                                    {userItem.subscribed ? 'Subscribed' : subscriptionInProgress === userItem.id ? 'Subscribing...' : 'Subscribe'}
                                                </button>
                                            </li>
                                        ))}
                                    </ul>
                                )}
                            </>
                        )}
                        <div className="flex justify-end gap-2 mt-4">
                            <button className="px-4 py-2" onClick={handleCloseUsersModal} disabled={subscriptionInProgress !== null}>
                                Close
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    )
}

interface PostContentProps {
    post: Post
    currentUserId: number | null
    highlightSelf: boolean
}

function PostContent({ post, currentUserId, highlightSelf }: PostContentProps) {
    const isSelf = highlightSelf && currentUserId !== null && post.authorId === currentUserId
    const [revealed, setRevealed] = useState(isSelf || post.visibility !== 'REQUEST_ONLY')

    useEffect(() => {
        setRevealed(isSelf || post.visibility !== 'REQUEST_ONLY')
    }, [post.visibility, isSelf])

    const displayName = isSelf ? 'You' : post.authorUsername

    return (
        <>
            {post.visibility === 'REQUEST_ONLY' && !revealed ? (
                <div className="mt-2 space-y-2">
                    <p className="text-sm text-gray-500">Hidden post. Click to reveal.</p>
                    <button
                        className="border rounded-md px-3 py-1 text-sm"
                        onClick={() => setRevealed(true)}
                    >
                        Show content
                    </button>
                </div>
            ) : (
                <p className="mt-2 whitespace-pre-wrap">{post.content}</p>
            )}
            <div className="text-xs text-gray-500 mt-2 flex justify-between">
                <span>by {displayName}</span>
                <span>{new Date(post.createdAt).toLocaleString()}</span>
            </div>
        </>
    )
}
